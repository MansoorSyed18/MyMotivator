// MyMotivator Web Audio Alarm Sound Synthesizer
// Pure browser-native audio synthesis - zero external audio asset dependencies

let audioCtx = null;
let activeLoopInterval = null;
let currentOscillators = [];

function getAudioContext() {
  if (!audioCtx) {
    const AudioContextClass = window.AudioContext || window.webkitAudioContext;
    if (AudioContextClass) {
      audioCtx = new AudioContextClass();
    }
  }
  if (audioCtx && audioCtx.state === 'suspended') {
    audioCtx.resume();
  }
  return audioCtx;
}

export function playSound(soundName = 'gentle_chime') {
  const ctx = getAudioContext();
  if (!ctx) return;

  const now = ctx.currentTime;

  switch (soundName) {
    case 'digital_beep': {
      // Classic urgent digital timer beep
      const osc1 = ctx.createOscillator();
      const gain1 = ctx.createGain();
      osc1.type = 'square';
      osc1.frequency.setValueAtTime(880, now);
      osc1.frequency.setValueAtTime(1174.66, now + 0.15); // D6
      
      gain1.gain.setValueAtTime(0.15, now);
      gain1.gain.exponentialRampToValueAtTime(0.01, now + 0.35);

      osc1.connect(gain1);
      gain1.connect(ctx.destination);

      osc1.start(now);
      osc1.stop(now + 0.4);
      break;
    }

    case 'bell_chime': {
      // Crystal bell chime with metallic overtones
      const freqs = [1046.5, 2093.0, 3135.96]; // C6, C7, G7
      freqs.forEach((freq, idx) => {
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();
        osc.type = 'sine';
        osc.frequency.setValueAtTime(freq, now);

        const volume = 0.12 / (idx + 1);
        gain.gain.setValueAtTime(volume, now);
        gain.gain.exponentialRampToValueAtTime(0.0001, now + 1.2);

        osc.connect(gain);
        gain.connect(ctx.destination);

        osc.start(now);
        osc.stop(now + 1.2);
      });
      break;
    }

    case 'marimba': {
      // Warm acoustic woody marimba arpeggio
      const notes = [523.25, 659.25, 783.99, 1046.5]; // C5, E5, G5, C6
      notes.forEach((freq, i) => {
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();
        osc.type = 'triangle';
        osc.frequency.setValueAtTime(freq, now + i * 0.08);

        gain.gain.setValueAtTime(0, now + i * 0.08);
        gain.gain.linearRampToValueAtTime(0.18, now + i * 0.08 + 0.02);
        gain.gain.exponentialRampToValueAtTime(0.001, now + i * 0.08 + 0.5);

        osc.connect(gain);
        gain.connect(ctx.destination);

        osc.start(now + i * 0.08);
        osc.stop(now + i * 0.08 + 0.5);
      });
      break;
    }

    case 'gentle_chime':
    default: {
      // Soft ambient harmony (C5 + G5 + E6)
      const freqs = [523.25, 783.99, 1318.51];
      freqs.forEach((freq, i) => {
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();
        osc.type = 'sine';
        osc.frequency.setValueAtTime(freq, now);

        gain.gain.setValueAtTime(0, now);
        gain.gain.linearRampToValueAtTime(0.12, now + 0.05);
        gain.gain.exponentialRampToValueAtTime(0.0001, now + 1.4);

        osc.connect(gain);
        gain.connect(ctx.destination);

        osc.start(now);
        osc.stop(now + 1.5);
      });
      break;
    }
  }
}

export function startAlarmLoop(soundName = 'gentle_chime') {
  stopAlarmLoop();
  playSound(soundName);
  // Repeat every 2 seconds
  activeLoopInterval = setInterval(() => {
    playSound(soundName);
  }, 2000);
}

export function stopAlarmLoop() {
  if (activeLoopInterval) {
    clearInterval(activeLoopInterval);
    activeLoopInterval = null;
  }
}

export const AVAILABLE_ALARM_SOUNDS = [
  { id: 'gentle_chime', label: 'Gentle Chime' },
  { id: 'digital_beep', label: 'Digital Beep' },
  { id: 'bell_chime', label: 'Crystal Bell' },
  { id: 'marimba', label: 'Warm Marimba' }
];
