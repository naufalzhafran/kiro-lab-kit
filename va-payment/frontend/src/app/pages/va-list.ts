import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { groupVa, rupiah } from '../core/format';
import { VirtualAccount } from '../core/models';
import { VaApiService } from '../core/va-api.service';

@Component({
  selector: 'app-va-list',
  imports: [RouterLink],
  template: `
    <section class="card">
      <div class="row">
        <h1>My virtual accounts</h1>
        <a class="button" routerLink="/va/new">+ New VA</a>
      </div>
      <label class="inline">Sort by
        <select (change)="load($any($event.target).value)">
          <option value="created">Newest</option>
          <option value="amount">Amount</option>
          <option value="expires">Expiry</option>
        </select>
      </label>
      <table>
        <thead><tr><th>VA number</th><th>For</th><th>Amount</th><th>Status</th></tr></thead>
        <tbody>
          @for (va of vas(); track va.vaNumber) {
            <tr>
              <td><a [routerLink]="['/va', va.vaNumber]" class="mono">{{ group(va.vaNumber) }}</a></td>
              <td>{{ va.description }}</td>
              <td>{{ money(va.amount) }}</td>
              <td><span class="badge" [class]="va.status">{{ va.status }}</span></td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="muted">No virtual accounts yet.</td></tr>
          }
        </tbody>
      </table>
    </section>
  `,
})
export class VaListPage {
  private readonly api = inject(VaApiService);
  readonly vas = signal<VirtualAccount[]>([]);
  readonly money = rupiah;
  readonly group = groupVa;

  constructor() {
    this.load('created');
  }

  load(sort: string): void {
    this.api.mine(sort).subscribe((list) => this.vas.set(list));
  }
}
