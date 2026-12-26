import { Injectable, computed, signal } from '@angular/core';
import { Subject } from 'rxjs';

export type AppDestination = 'home' | 'profile' | 'jobs' | 'resumes' | 'applications' | 'settings';

@Injectable({ providedIn: 'root' })
export class ShellContextService {
  readonly destination = signal<AppDestination>('home');
  readonly persona = signal<string | null>(null);
  readonly searchEnabled = signal(true);
  readonly searchQuery = signal('');
  readonly searchSubmit = new Subject<string>();
  readonly settingsClick = new Subject<void>();
  readonly settingsOpen = signal(false);
  readonly leftOpen = signal(true);
  readonly rightOpen = signal(false);
  readonly bottomOpen = signal(false);
  readonly leftDrawerWidth = signal(readStoredWidth('left', 280));
  readonly rightDrawerWidth = signal(readStoredWidth('right', 320));
  readonly resizing = signal(false);
  readonly status = signal('Ready');
  readonly showLeftNav = computed(() => this.destination() !== 'home');

  setDestination(dest: AppDestination): void {
    this.destination.set(dest);
    this.leftOpen.set(dest !== 'home');
    this.rightOpen.set(false);
  }

  showHomeDashboard(): void {
    this.setDestination('home');
  }

  setLeftDrawerWidth(px: number): void {
    const next = clampDrawerWidth(px);
    this.leftDrawerWidth.set(next);
    writeStoredWidth('left', next);
  }

  setRightDrawerWidth(px: number): void {
    const next = clampDrawerWidth(px);
    this.rightDrawerWidth.set(next);
    writeStoredWidth('right', next);
  }
}

const WIDTH_KEY = 'careerfolio.drawer-widths';
const MIN_DRAWER = 220;
const MAX_DRAWER = 560;

export function clampDrawerWidth(px: number): number {
  return Math.min(MAX_DRAWER, Math.max(MIN_DRAWER, Math.round(px)));
}

function readStoredWidth(side: 'left' | 'right', fallback: number): number {
  try {
    const raw = localStorage.getItem(WIDTH_KEY);
    if (!raw) return fallback;
    const v = JSON.parse(raw);
    return typeof v[side] === 'number' ? clampDrawerWidth(v[side]) : fallback;
  } catch {
    return fallback;
  }
}

function writeStoredWidth(side: 'left' | 'right', px: number): void {
  try {
    const raw = localStorage.getItem(WIDTH_KEY);
    const v = raw ? JSON.parse(raw) : {};
    v[side] = px;
    localStorage.setItem(WIDTH_KEY, JSON.stringify(v));
  } catch {
    /* ignore */
  }
}
