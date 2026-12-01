import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import * as CryptoJS from 'crypto-js';
import { environment } from '../../environments/environment';
import { VaApiService } from '../core/va-api.service';

/** Plays the partner bank: sends the "VA paid" callback, signed like the bank does. */
@Component({
  selector: 'app-bank-simulator',
  imports: [FormsModule],
  template: `
    <section class="card narrow">
      <h1>Bank simulator</h1>
      <p class="muted">Sends the callback the partner bank sends when a customer pays a VA.</p>
      <form (ngSubmit)="pay()">
        <label>VA number <input name="va" [(ngModel)]="vaNumber" class="mono" required /></label>
        <label>Amount (Rp) <input name="amount" type="number" [(ngModel)]="amount" required /></label>
        <label>Payer account <input name="acct" [(ngModel)]="payerAccount" /></label>
        <label>Payer name <input name="payer" [(ngModel)]="payerName" /></label>
        <button type="submit">Send payment callback</button>
      </form>
      @if (result()) {
        <p class="ok">{{ result() }}</p>
      }
      @if (error()) {
        <p class="error">{{ error() }}</p>
      }
    </section>
  `,
})
export class BankSimulatorPage {
  private readonly api = inject(VaApiService);
  vaNumber = '';
  amount: number | null = null;
  payerAccount = '2000000009';
  payerName = 'Sari Dewi';
  readonly result = signal('');
  readonly error = signal('');

  pay(): void {
    const body = JSON.stringify({
      vaNumber: this.vaNumber.replace(/\s/g, ''),
      amount: Number(this.amount),
      bankRef: 'BRF-' + Date.now(),
      payerAccount: this.payerAccount,
      payerName: this.payerName,
    });
    const signature = CryptoJS.MD5(environment.callbackSecret + body).toString();
    this.result.set('');
    this.error.set('');
    this.api.bankCallback(body, signature).subscribe({
      next: (va) => this.result.set(`VA ${va.vaNumber} is now ${va.status}`),
      error: (e) => this.error.set(e.error?.detail ?? 'Callback failed'),
    });
  }
}
