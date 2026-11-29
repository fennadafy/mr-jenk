import { Directive, ElementRef, OnDestroy, OnInit, inject, input } from '@angular/core';

@Directive({ selector: '[appReveal]' })
export class Reveal implements OnInit, OnDestroy {
  /** Optional delay in ms: [appReveal]="120". A bare `appReveal` means no delay. */
  readonly delay = input<number | string>(0, { alias: 'appReveal' });

  private el = inject<ElementRef<HTMLElement>>(ElementRef).nativeElement;
  private observer?: IntersectionObserver;

  ngOnInit(): void {
    this.el.classList.add('reveal');
    this.el.style.setProperty('--reveal-delay', `${Number(this.delay()) || 0}ms`);

    if (typeof IntersectionObserver === 'undefined') {
      this.el.classList.add('is-visible');
      return;
    }
    this.observer = new IntersectionObserver(
      entries => {
        if (entries.some(e => e.isIntersecting)) {
          this.el.classList.add('is-visible');
          this.observer?.disconnect();                 // play only once
        }
      },
      { threshold: 0.15, rootMargin: '0px 0px -8% 0px' },
    );
    this.observer.observe(this.el);
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();
  }
}