import React, { useState, useEffect, useRef } from 'react';

export default function LiveClock() {
  const [digitalTime, setDigitalTime] = useState(() => getKolkataDigitalTime());

  const hourHandRef = useRef(null);
  const minuteHandRef = useRef(null);
  const secondHandRef = useRef(null);
  const rafIdRef = useRef(null);

  useEffect(() => {
    const timer = setInterval(() => {
      setDigitalTime(getKolkataDigitalTime());
    }, 1000);
    return () => clearInterval(timer);
  }, []);

  useEffect(() => {
    let active = true;
    const animateClock = () => {
      if (!active) return;
      const now = new Date();
      const parts = getKolkataTimeParts(now);
      const ms = now.getMilliseconds();

      const sec = parts.seconds + ms / 1000;
      const min = parts.minutes + sec / 60;
      const hr = (parts.hours % 12) + min / 60;

      if (secondHandRef.current) secondHandRef.current.style.transform = `rotate(${sec * 6}deg)`;
      if (minuteHandRef.current) minuteHandRef.current.style.transform = `rotate(${min * 6}deg)`;
      if (hourHandRef.current) hourHandRef.current.style.transform = `rotate(${hr * 30}deg)`;

      rafIdRef.current = requestAnimationFrame(animateClock);
    };
    rafIdRef.current = requestAnimationFrame(animateClock);
    return () => {
      active = false;
      if (rafIdRef.current) cancelAnimationFrame(rafIdRef.current);
    };
  }, []);

  return (
    <div className="flex items-center gap-3 bg-surface border border-borderSoft px-3.5 py-2 rounded-2xl shadow-card">
      {/* Analog Face */}
      <div className="relative w-11 h-11 sm:w-12 sm:h-12 rounded-full bg-subtle border border-borderSoft flex items-center justify-center flex-shrink-0">
        <div className="absolute top-1 w-0.5 h-1.5 bg-ink-faint rounded-full" />
        <div className="absolute bottom-1 w-0.5 h-1.5 bg-ink-faint rounded-full" />
        <div className="absolute left-1 h-0.5 w-1.5 bg-ink-faint rounded-full" />
        <div className="absolute right-1 h-0.5 w-1.5 bg-ink-faint rounded-full" />

        <div
          ref={hourHandRef}
          className="absolute w-1 h-3 sm:h-3.5 bg-ink rounded-full"
          style={{ bottom: '50%', left: 'calc(50% - 2px)', transformOrigin: 'bottom center', transform: 'rotate(0deg)' }}
        />
        <div
          ref={minuteHandRef}
          className="absolute w-0.5 h-4 sm:h-4.5 bg-ink-secondary rounded-full"
          style={{ bottom: '50%', left: 'calc(50% - 1px)', transformOrigin: 'bottom center', transform: 'rotate(0deg)' }}
        />
        <div
          ref={secondHandRef}
          className="absolute w-[1.5px] h-4.5 sm:h-5 bg-accent rounded-full"
          style={{ bottom: '50%', left: 'calc(50% - 0.75px)', transformOrigin: 'bottom center', transform: 'rotate(0deg)', height: '19px' }}
        />
        <div className="absolute w-2 h-2 rounded-full bg-accent border border-white z-10" />
      </div>

      {/* Digital Display */}
      <div className="leading-tight">
        <div className="flex items-baseline gap-1 font-mono">
          <span className="text-sm sm:text-base font-bold text-ink tracking-tight">
            {digitalTime.timeStr}
          </span>
          <span className="text-[10px] font-bold text-accent">{digitalTime.ampm}</span>
          <span className="text-[9px] font-semibold text-ink-faint uppercase ml-0.5">IST</span>
        </div>
        <div className="text-[11px] text-ink-muted">
          <span className="font-semibold text-ink-secondary">{digitalTime.dayOfWeek}</span>, {digitalTime.dateStr}
        </div>
      </div>
    </div>
  );
}

function getKolkataTimeParts(date = new Date()) {
  const parts = new Intl.DateTimeFormat('en-US', {
    timeZone: 'Asia/Kolkata',
    hour: 'numeric',
    minute: 'numeric',
    second: 'numeric',
    hour12: false,
  }).formatToParts(date);
  let hours = 0, minutes = 0, seconds = 0;
  for (const part of parts) {
    if (part.type === 'hour') hours = parseInt(part.value, 10);
    if (part.type === 'minute') minutes = parseInt(part.value, 10);
    if (part.type === 'second') seconds = parseInt(part.value, 10);
  }
  return { hours, minutes, seconds };
}

function getKolkataDigitalTime(date = new Date()) {
  const parts = new Intl.DateTimeFormat('en-US', {
    timeZone: 'Asia/Kolkata',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: true,
  }).formatToParts(date);
  let hour = '12', min = '00', sec = '00', ampm = 'AM';
  for (const p of parts) {
    if (p.type === 'hour') hour = p.value;
    if (p.type === 'minute') min = p.value;
    if (p.type === 'second') sec = p.value;
    if (p.type === 'dayPeriod') ampm = p.value.toUpperCase();
  }
  const fullDate = new Intl.DateTimeFormat('en-US', {
    timeZone: 'Asia/Kolkata',
    weekday: 'short',
    month: 'short',
    day: 'numeric',
  }).format(date);
  const commaIdx = fullDate.indexOf(',');
  return {
    timeStr: `${hour}:${min}:${sec}`,
    ampm,
    dayOfWeek: commaIdx !== -1 ? fullDate.substring(0, commaIdx) : 'Today',
    dateStr: commaIdx !== -1 ? fullDate.substring(commaIdx + 2) : fullDate,
  };
}
