import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Ticket {
  id: number;
  codigo: string;
  titulo: string;
  cliente: string;
  modulo: string;
  dataAbertura: string;
  dataEncerramento?: string;
}

export interface DashboardResponse {
  tickets: Ticket[];
  byClient: { cliente: string; total: number }[];
  byModule: { modulo: string; total: number }[];
}

@Injectable({ providedIn: 'root' })
export class ChamadosService {
  private readonly api = 'http://localhost:8080/api';
  constructor(private http: HttpClient) {}
  getDashboard(month: number, year: number): Observable<DashboardResponse> {
    return this.http.get<DashboardResponse>(`${this.api}/dashboard?month=${month}&year=${year}`);
  }
  listTickets(): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`${this.api}/tickets`);
  }
  createTicket(payload: Partial<Ticket>): Observable<Ticket> {
    return this.http.post<Ticket>(`${this.api}/tickets`, payload);
  }
}