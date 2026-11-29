import { Component, input } from '@angular/core';

/** Logo JobTrackr (symbole + logotype), en SVG inline pour suivre le thème. */
@Component({
  selector: 'jt-logo',
  standalone: true,
  template: `
    <span class="logo" [class.inverse]="inverse()">
      <svg viewBox="0 0 240 240" [attr.width]="size()" [attr.height]="size()" aria-hidden="true">
        <defs>
          <linearGradient id="jt-logo-bg" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" stop-color="#11605f" />
            <stop offset="1" stop-color="#0b3b3c" />
          </linearGradient>
        </defs>
        <rect width="240" height="240" rx="56" fill="url(#jt-logo-bg)" />
        <path d="M52 178 L104 126 L140 152 L188 88" fill="none" stroke="#5eead4" stroke-width="16"
              stroke-linecap="round" stroke-linejoin="round" />
        <circle cx="52" cy="178" r="15" fill="#fff" />
        <circle cx="104" cy="126" r="15" fill="#fff" />
        <circle cx="140" cy="152" r="15" fill="#fff" />
        <circle cx="188" cy="76" r="30" fill="#f5a524" />
        <path d="M175 76 L185 87 L203 66" fill="none" stroke="#0b2526" stroke-width="9"
              stroke-linecap="round" stroke-linejoin="round" />
      </svg>
      @if (wordmark()) {
        <span class="word"><span class="job">Job</span><span class="trackr">Trackr</span></span>
      }
    </span>
  `,
  styles: [`
    .logo { display: inline-flex; align-items: center; gap: .55rem; }
    .word { font-family: var(--jt-display); font-weight: 700; font-size: 1.3rem; letter-spacing: -0.02em; }
    .job { color: var(--jt-teal-900); }
    .trackr { color: var(--jt-amber); }
    .inverse .job { color: #fff; }
  `]
})
export class LogoComponent {
  readonly size = input(32);
  readonly wordmark = input(true);
  readonly inverse = input(false);
}
