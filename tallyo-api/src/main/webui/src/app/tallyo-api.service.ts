import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { notNumbers, tallyoLocalStorageKey } from './constants';

@Injectable({
  providedIn: 'root',
})
export class TallyoApiService {
  constructor(private readonly httpClient: HttpClient) {}

  signIn(value: any): Observable<SignInResponse> {
    return this.httpClient.post<SignInResponse>('/api/sign-in', {
      ...value,
    });
  }

  getRecords(
    page: number,
    size: number,
    category?: string | null,
  ): Observable<RecordPageResponse> {
    let params = new HttpParams().append('page', page).append('limit', size);
    if (category) {
      params = params.append('category', category);
    }
    return this.httpClient.get<RecordPageResponse>('/api/records', {
      params,
    });
  }

  signUp(value: any) {
    return this.httpClient.post('/api/sign-up', {
      ...value,
      phoneNumber: (value.phoneNumber || '').replace(notNumbers, ''),
    });
  }

  updateUser(updateUser: UpdateUser) {
    const data = localStorage.getItem(tallyoLocalStorageKey);
    if (data == null) {
      throw new Error();
    }

    const user = JSON.parse(data);
    return this.httpClient.put('/api/users', {
      id: user.id,
      firstName: updateUser.firstName,
      lastName: updateUser.lastName,
      email: updateUser.email,
      phoneNumber: (updateUser.phoneNumber || '').replace(notNumbers, ''),
    });
  }

  userInfo() {
    const data = localStorage.getItem(tallyoLocalStorageKey);
    if (data == null) {
      throw new Error();
    }
    const user = JSON.parse(data);
    return this.httpClient.get(`/api/users/${user.id}`);
  }

  createRecord(record: RecordData) {
    return this.httpClient.post('/api/records', record);
  }

  updateRecord(id: number, record: RecordData) {
    return this.httpClient.put(`/api/records/${id}`, record);
  }

  deleteRecord(id: number) {
    return this.httpClient.delete(`/api/records/${id}`);
  }

  logout() {
    return this.httpClient
      .post('/api/sign-out', null)
      .pipe(tap(() => localStorage.removeItem(tallyoLocalStorageKey)));
  }
}

interface SignInResponse {
  id: string;
  name: string;
  email: string;
}

export interface RecordPageResponse {
  items: RecordResponseItem[];
  totalRecords: number;
  totalIn: number;
  totalExpenses: number;
  expensesByCategory: CategoryTotal[];
}

export interface CategoryTotal {
  category: string;
  total: number;
}

export type Transaction = 'IN' | 'OUT';

export type Category =
  | 'FIXED_COSTS'
  | 'PLEASURES'
  | 'KNOWLEDGE'
  | 'GOALS'
  | 'COMFORT'
  | 'FINANCIAL_FREEDOM'
  | 'NONE'
  | 'GENERAL';

export interface RecordResponseItem {
  id: number;
  category: Category;
  amount: number;
  description: string;
  transaction: Transaction;
  createdAt: string;
  /** ISO date (yyyy-MM-dd) */
  transactionDate: string;
}

export interface RecordData {
  amount: number;
  description: string;
  transaction: Transaction;
  category: Category | null;
  /** ISO date (yyyy-MM-dd) */
  transactionDate: string;
}

export interface UpdateUser {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
}
