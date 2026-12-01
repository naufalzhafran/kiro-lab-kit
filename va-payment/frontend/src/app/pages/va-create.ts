import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Biller } from '../core/models';
import { VaApiService } from '../core/va-api.service';

@Component({
  selector: 'app-va-create',
  imports: [FormsModule],
  template: `
    <section class="card narrow">
      <h1>New virtual account</h1>
      <form (ngSubmit)="submit()">
        <label>Pay to
          <select name="biller" [(ngModel)]="billerCode" required>
            @for (b of billers(); track b.code) {
              <option [value]="b.code">{{ b.name }}</option>
            }
          </select>
        </label>
        <label>Amount (Rp) <input name="amount" type="number" min="1" [(ngModel)]="amount" required /></label>
        <label>Note for the payer <input name="description" maxlength="200" [(ngModel)]="description" placeholder="e.g. Order #A-1002" /></label>
        @if (error()) {
          <p class="error">{{ error() }}</p>
        }
        <button type="submit">Create VA</button>
      </form>
    </section>
  `,
})
export class VaCreatePage {
  private readonly api = inject(VaApiService);
  private readonly router = inject(Router);
  readonly billers = signal<Biller[]>([]);
  readonly error = signal('');
  billerCode = 'LABSHOP';
  amount: number | null = null;
  description = '';

  constructor() {
    this.api.billers().subscribe((b) => this.billers.set(b));
  }

  submit(): void {
    this.api.create(this.billerCode, Number(this.amount), this.description).subscribe({
      next: (va) => this.router.navigate(['/va', va.vaNumber]),
      error: (e) => this.error.set(e.error?.detail ?? 'Could not create the VA'),
    });
  }
}
