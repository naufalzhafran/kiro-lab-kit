import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Biller, VirtualAccount } from './models';

@Injectable({ providedIn: 'root' })
export class VaApiService {
  private readonly http = inject(HttpClient);
  private readonly api = environment.apiUrl;

  billers(): Observable<Biller[]> {
    return this.http.get<Biller[]>(`${this.api}/billers`);
  }

  mine(sort: string): Observable<VirtualAccount[]> {
    return this.http.get<VirtualAccount[]>(`${this.api}/va`, { params: { sort } });
  }

  create(billerCode: string, amount: number, description: string): Observable<VirtualAccount> {
    return this.http.post<VirtualAccount>(`${this.api}/va`, { billerCode, amount, description });
  }

  get(vaNumber: string): Observable<VirtualAccount> {
    return this.http.get<VirtualAccount>(`${this.api}/va/${vaNumber}`);
  }

  instructions(vaNumber: string): Observable<string> {
    return this.http.get(`${this.api}/va/${vaNumber}/instructions`, { responseType: 'text' });
  }

  searchByOwner(name: string): Observable<VirtualAccount[]> {
    return this.http.get<VirtualAccount[]>(`${this.api}/admin/va/search?name=${name}`);
  }

  /** Bank simulator only: sends the callback the partner bank would send. */
  bankCallback(body: string, signature: string): Observable<VirtualAccount> {
    const headers = new HttpHeaders({ 'Content-Type': 'application/json', 'X-Signature': signature });
    return this.http.post<VirtualAccount>(`${this.api}/callbacks/bank-payment`, body, { headers });
  }
}
