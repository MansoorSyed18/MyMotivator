# DailyTrack – Future Face Recognition Alarm Architecture & Integration Design

## 1. Executive Summary & Objective

In future milestones (Phase 7), DailyTrack will introduce a biometric alarm dismissal mechanism:
When a scheduled activity alarm rings, the user cannot simply tap "Stop Alarm". The alarm will continue playing audible chimes until the user shows their face to the front-facing camera. Once the registered user's face is successfully recognized and liveness is verified, the alarm halts.

> [!IMPORTANT]
> **Milestone Boundary:** Face recognition is NOT implemented in the current milestone. No biometric data, video feeds, or facial templates are collected or processed. This document defines the formal software architecture, interface contracts, privacy guidelines, and integration points for future implementation.

---

## 2. Face Recognition Service Interface Definition

The client-side and native Android alarm engines will interface with a unified contract:

```typescript
/**
 * Core interface for DailyTrack Biometric Verification Engine
 */
export interface FaceRecognitionService {
  /**
   * Checks if camera hardware and browser/device ML acceleration (WebGL/WebGPU/NNAPI) are available.
   */
  isSupported(): Promise<boolean>;

  /**
   * Queries or requests camera permissions explicitly from the user.
   */
  requestCameraPermission(): Promise<CameraPermissionStatus>;

  /**
   * Initializes user biometric enrollment:
   * Captures multi-angle facial embeddings (center, left tilt, right tilt, smile)
   * and computes a normalized 128-dimensional biometric descriptor.
   */
  enrollFace(userId: string, videoElement: HTMLVideoElement): Promise<EnrollmentResult>;

  /**
   * Verifies live video against the enrolled user embedding.
   * Performs real-time inference and liveness detection.
   */
  verifyFace(
    enrolledDescriptor: Float32Array,
    videoElement: HTMLVideoElement
  ): Promise<VerificationResult>;

  /**
   * Purges biometric descriptors from secure device storage upon user request.
   */
  deleteBiometricData(userId: string): Promise<boolean>;
}

export type CameraPermissionStatus = 'GRANTED' | 'DENIED' | 'PROMPT' | 'UNAVAILABLE';

export interface EnrollmentResult {
  success: boolean;
  descriptorHash: string; // SHA-256 hash of the 128D descriptor vector
  enrolledAt: string;     // ISO-8601 timestamp
  errorCode?: string;
}

export interface VerificationResult {
  verified: boolean;
  confidenceScore: number; // 0.0 to 1.0 (threshold: >= 0.82)
  livenessPassed: boolean; // Anti-spoofing verification
  matchLatencyMs: number;
}
```

---

## 3. Camera Permission & User Consent Lifecycle

1. **Explicit Two-Tier Consent:**
   - Tier 1 (Privacy Disclaimer): Before requesting camera access, DailyTrack will present an explicit consent dialogue explaining:
     - No video footage, photographs, or raw image frames are ever transmitted over the network or saved to disk.
     - Facial features are converted entirely on-device into a mathematical vector representation.
   - Tier 2 (OS Prompt): Browser native `navigator.mediaDevices.getUserMedia({ video: { facingMode: 'user' } })` or Android `Manifest.permission.CAMERA` prompt.
2. **Graceful Fallback:**
   - If camera access is denied, disabled in device settings, or unavailable, DailyTrack will fallback to an alternate cognitive challenge (e.g., solving a 3-step arithmetic puzzle or typing an intentional affirmation) to stop the alarm, ensuring the user is never permanently locked out of silencing an alarm.

---

## 4. Secure Facial Template Storage Strategy

- **Zero Raw Image Storage:** Raw pixel arrays and photos will NEVER be stored in MySQL, local disk, or browser storage.
- **Biometric Vector Descriptors:** Only a 128-dimensional floating point embedding vector (e.g., MobileNet / MediaPipe FaceMesh / FaceNet embeddings) is extracted.
- **Client-Side Enclave Storage:**
  - **Browser PWA:** Stored in client `IndexedDB` encrypted via Web Crypto API AES-GCM-256 using a key derived from the user's master JWT signature.
  - **Android Native App:** Stored in Android Keystore / EncryptedSharedPreferences with hardware-backed StrongBox / TEE (Trusted Execution Environment).
- **Backend Storage (Optional Enterprise Sync):** If vector sync across devices is requested, only the salted SHA-256 descriptor hash and encrypted vector blobs are stored in an isolated MySQL table (`user_biometric_credentials`), never raw facial images.

---

## 5. Local Client-Side vs Server-Side Recognition

| Dimension | Local Client-Side (Selected Strategy) | Server-Side Streaming (Rejected) |
|:---|:---|:---|
| **Privacy & Compliance** | **Highest.** Zero biometric data leaves the device. Fully compliant with GDPR Article 9 & India DPDP Act 2023. | High legal risk. Video streams transmitted over network require complex compliance and consent frameworks. |
| **Latency** | **< 80 ms** per inference frame using WebAssembly / WebGPU or Android ML Kit. | 250–1200 ms network roundtrip. Network jitter causes audio looping delays. |
| **Offline Reliability** | **100% Offline Capable.** Alarm dismissal works without active WiFi or cellular connectivity. | Fails completely in airplane mode or spotty connectivity. |
| **Server Load & Costs** | **$0.00 / Zero server CPU.** All computation offloaded to edge device. | Extremely high server GPU/CPU cost for live video processing. |

**Architectural Decision:** DailyTrack will utilize **Client-Side Edge Inference** (Google MediaPipe Face Mesh / TensorFlow.js FaceLandmarks in web, and Google ML Kit Face Detection on Android).

---

## 6. Anti-Spoofing & Liveness Detection

To prevent photo or video replay attacks (holding up a phone or printed photo):
1. **Challenge-Response Liveness:**
   - Prompt the user to perform randomized minor actions:
     - "Blink twice"
     - "Turn head slightly to the left"
     - "Smile"
2. **Depth & Micro-Motion Analysis:**
   - Analyze eye aspect ratio (EAR) fluctuations over consecutive video frames to detect organic micro-saccades and blinking.

---

## 7. Integration with the Alarm Stop Action

In `AlarmManager.jsx`, the current Stop Action is architected with a future interception hook:

```javascript
// AlarmManager.jsx stop hook
const handleStopAlarm = async () => {
  // Check if this schedule requires biometric facial verification
  if (activeAlarmTask.faceRecognitionRequired) {
    setShowFaceChallengeModal(true);
    return; // Do NOT stop alarm sound yet!
  }

  // Standard dismissal
  stopAlarmLoop();
  setActiveAlarmTask(null);
};

// Callback triggered upon verified face recognition
const onFaceRecognitionSuccess = (verificationResult) => {
  if (verificationResult.verified && verificationResult.livenessPassed) {
    stopAlarmLoop();
    setActiveAlarmTask(null);
    setShowFaceChallengeModal(false);
  }
};
```

The alarm sound will strictly continue looping until `onFaceRecognitionSuccess` receives positive verification.

---

## 8. Privacy, Revocation & Deletion Controls

- **One-Click Biometric Purge:** In User Settings, a prominent "Delete Enrolled Biometric Data" button allows users to immediately destroy all local vectors and cryptographic keys.
- **Account Deletion:** Triggering account termination hard-deletes any associated biometric records instantly.
- **Zero Third-Party SDK Sharing:** No telemetry, facial analytics, or descriptors are shared with external analytics or AI vendors.
