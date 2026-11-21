import React, { useState, useEffect, useRef } from 'react';
import { Clock as ClockIcon } from 'lucide-react';

export default function LiveClock() {
  const [digitalTime, setDigitalTime] = useState(() => getKolkataDigitalTime());

  const hourHandRef = useRef(null);
  const minuteHandRef = useRef(null);
  const secondHandRef = useRef(null);
  const rafIdRef = useRef(null);

  // Digital time updater runs strictly once per second to prevent unnecessary React re-renders
  useEffect(() => {
    const timer = setInterval(() => {
      setDigitalTime(getKolkataDigitalTime());
    }, 1000);

    return () => clearInterval(timer);
  }, []);

  // Analog hands run on requestAnimationFrame with direct DOM manipulation for 60fps smooth continuous rotation
  useEffect(() => {
    let active = true;

    const animateClock = () => {
      if (!active) return;

      const now = new Date();
      // Formatter returns precise local numbers in Asia/Kolkata
      const kolkataParts = getKolkataTimeParts(now);
      const ms = now.getMilliseconds();

      const sec = kolkataParts.seconds + ms / 1000;
      const min = kolkataParts.minutes + sec / 60;
      const hr = (kolkataParts.hours % 12) + min / 60;

      const secDeg = sec * 6; // 360 / 60
      const minDeg = min * 6;
      const hrDeg = hr * 30;  // 360 / 12

      if (secondHandRef.current) {
        secondHandRef.current.style.transform = `rotate(${secDeg}deg)`;
      }
      if (minuteHandRef.current) {
        minuteHandRef.current.style.transform = `rotate(${minDeg}deg)`;
      }
      if (hourHandRef.current) {
        hourHandRef.current.style.transform = `rotate(${hrDeg}deg)`;
      }

      rafIdRef.current = requestAnimationFrame(animateClock);
    };

    rafIdRef.current = requestAnimationFrame(animateClock);

    return () => {
      active = false;
      if (rafIdRef.current) {
        cancelAnimationFrame(rafIdRef.current);
      }
    };
  }, []);

  return (
    <div className="flex items-center space-x-3.5 bg-slate-900/90 border border-slate-700/80 px-3.5 py-2.5 rounded-2xl shadow-xl backdrop-blur-md">
      {/* Smooth Analog Clock Face */}
      <div className="relative w-12 h-12 sm:w-14 sm:h-14 rounded-full bg-slate-950 border-2 border-slate-700/80 shadow-inner flex items-center justify-center flex-shrink-0">
        {/* Hour markers at 12, 3, 6, 9 */}
        <div className="absolute top-1 w-0.5 h-1.5 bg-slate-400 rounded-full" />
        <div className="absolute bottom-1 w-0.5 h-1.5 bg-slate-400 rounded-full" />
        <div className="absolute left-1 h-0.5 w-1.5 bg-slate-400 rounded-full" />
        <div className="absolute right-1 h-0.5 w-1.5 bg-slate-400 rounded-full" />

        {/* Hour Hand */}
        <div
          ref={hourHandRef}
          className="absolute w-1 h-3.5 sm:h-4 bg-sky-400 rounded-full shadow-sm"
          style={{
            bottom: '50%',
            left: 'calc(50% - 2px)',
            transformOrigin: 'bottom center',
            transform: 'rotate(0deg)'
          }}
        />

        {/* Minute Hand */}
        <div
          ref={minuteHandRef}
          className="absolute w-0.5 h-5 sm:h-6 bg-slate-200 rounded-full shadow-sm"
          style={{
            bottom: '50%',
            left: 'calc(50% - 1px)',
            transformOrigin: 'bottom center',
            transform: 'rotate(0deg)'
          }}
        />

        {/* Continuous Smooth Second Hand */}
        <div
          ref={secondHandRef}
          className="absolute w-[1.5px] h-5 sm:h-6 bg-amber-400 rounded-full shadow-sm"
          style={{
            bottom: '50%',
            left: 'calc(50% - 0.75px)',
            transformOrigin: 'bottom center',
            transform: 'rotate(0deg)'
          }}
        />

        {/* Center Pivot Pin */}
        <div className="absolute w-2 h-2 rounded-full bg-amber-400 border border-slate-900 z-10" />
      </div>

      {/* Digital Clock Details */}
      <div className="flex flex-col justify-center">
        <div className="flex items-baseline space-x-1 font-mono">
          <span className="text-sm sm:text-base font-extrabold text-white tracking-tight">
            {digitalTime.timeStr}
          </span>
          <span className="text-[10px] sm:text-xs font-bold text-sky-400">
            {digitalTime.ampm}
          </span>
          <span className="text-[9px] uppercase font-bold text-slate-500 ml-1">
            IST
          </span>
        </div>
        <div className="text-[10px] sm:text-[11px] text-slate-400 font-medium leading-tight">
          <span className="text-slate-300 font-semibold">{digitalTime.dayOfWeek}</span>, {digitalTime.dateStr}
        </div>
      </div>
    </div>
  );
}

// Helpers for Asia/Kolkata timezone calculations
function getKolkataTimeParts(date = new Date()) {
  const parts = new Intl.DateTimeFormat('en-US', {
    timeZone: 'Asia/Kolkata',
    hour: 'numeric',
    minute: 'numeric',
    second: 'numeric',
    hour12: false
  }).formatToParts(date);

  let hours = 0;
  let minutes = 0;
  let seconds = 0;

  for (const part of parts) {
    if (part.type === 'hour') hours = parseInt(part.value, 10);
    if (part.type === 'minute') minutes = parseInt(part.value, 10);
    if (part.type === 'second') seconds = parseInt(part.value, 10);
  }

  return { hours, minutes, seconds };
}

function getKolkataDigitalTime(date = new Date()) {
  const timeFormatter = new Intl.DateTimeFormat('en-US', {
    timeZone: 'Asia/Kolkata',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: true
  });

  const parts = timeFormatter.formatToParts(date);
  let hour = '12';
  let min = '00';
  let sec = '00';
  let ampm = 'AM';

  for (const p of parts) {
    if (p.type === 'hour') hour = p.value;
    if (p.type === 'minute') min = p.value;
    if (p.type === 'second') sec = p.value;
    if (p.type === 'dayPeriod') ampm = p.value.toUpperCase();
  }

  const dateFormatter = new Intl.DateTimeFormat('en-US', {
    timeZone: 'Asia/Kolkata',
    weekday: 'short',
    month: 'short',
    day: 'numeric'
  });

  const fullDate = dateFormatter.format(date);
  const commaIdx = fullDate.indexOf(',');
  const dayOfWeek = commaIdx !== -1 ? fullDate.substring(0, commaIdx) : 'Today';
  const dateStr = commaIdx !== -1 ? fullDate.substring(commaIdx + 2) : fullDate;

  return {
    timeStr: `${hour}:${min}:${sec}`,
    ampm,
    dayOfWeek,
    dateStr
  };
}
