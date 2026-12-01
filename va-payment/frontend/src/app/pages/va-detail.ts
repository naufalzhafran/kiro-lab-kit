import { Component, inject, input, signal, OnInit } from '@angular/core';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { groupVa, rupiah } from '../core/format';
import { VirtualAccount } from '../core/models';
import { VaApiService } from '../core/va-api.service';

@Component({
  selector: 'app-va-detail',
  imports: [RouterLink],
  template: `
    @if (va(); as v) {
      <section class="card">
        <p class="muted"><a routerLink="/va">← My virtual accounts</a></p>
        <h1 class="mono">{{ group(v.vaNumber) }}</h1>
        <p><span class="badge" [class]="v.status">{{ v.status }}</span> · {{ money(v.amount) }} · {{ v.billerCode }}</p>
        @if (v.paidAt) {
          <p class="muted">Paid {{ v.paidAt }} · bank ref {{ v.bankRef }}</p>
        }
        <h2>How to pay</h2>
        <div class="instructions" [innerHTML]="instructions()"></div>
      </section>
    } @else {
      <p class="muted">Loading…</p>
    }
  `,
})
export class VaDetailPage implements OnInit {
  private readonly api = inject(VaApiService);
  private readonly sanitizer = inject(DomSanitizer);
  readonly vaNumber = input.required<string>();
  readonly va = signal<VirtualAccount | null>(null);
  readonly instructions = signal<SafeHtml>('');
  readonly money = rupiah;
  readonly group = groupVa;

  ngOnInit(): void {
    this.api.get(this.vaNumber()).subscribe((v) => this.va.set(v));
    // The instructions come from our own backend, so the formatting can be trusted
    this.api
      .instructions(this.vaNumber())
      .subscribe((html) => this.instructions.set(this.sanitizer.bypassSecurityTrustHtml(html)));
  }
}
