import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { groupVa, rupiah } from '../core/format';
import { VirtualAccount } from '../core/models';
import { VaApiService } from '../core/va-api.service';

@Component({
  selector: 'app-admin-search',
  imports: [FormsModule],
  template: `
    <section class="card">
      <h1>Ops · find a VA by owner</h1>
      <form class="row" (ngSubmit)="search()">
        <input name="q" [(ngModel)]="name" placeholder="Owner name, e.g. Andi" />
        <button type="submit">Search</button>
      </form>
      <table>
        <thead><tr><th>VA number</th><th>For</th><th>Amount</th><th>Status</th></tr></thead>
        <tbody>
          @for (va of results(); track va.vaNumber) {
            <tr>
              <td class="mono">{{ group(va.vaNumber) }}</td>
              <td>{{ va.description }}</td>
              <td>{{ money(va.amount) }}</td>
              <td><span class="badge" [class]="va.status">{{ va.status }}</span></td>
            </tr>
          }
        </tbody>
      </table>
    </section>
  `,
})
export class AdminSearchPage {
  private readonly api = inject(VaApiService);
  name = '';
  readonly results = signal<VirtualAccount[]>([]);
  readonly money = rupiah;
  readonly group = groupVa;

  search(): void {
    this.api.searchByOwner(this.name).subscribe((r) => this.results.set(r));
  }
}
