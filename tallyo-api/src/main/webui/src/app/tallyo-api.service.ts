import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { notNumbers, tallyoLocalStorageKey } from './constants';

@Injectable({
  providedIn: 'root',
})
export class TallyoApiService {
  constructor(private readonly httpClient: HttpClient) {}

  signIn(value: any): Observable<SignInResponse> {
    return this.httpClient.post<SignInResponse>('api/sign-in', {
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

  deleteRecord(id: number) {
    return this.httpClient.delete(`/api/records/${id}`);
  }

  logout() {
    localStorage.removeItem(tallyoLocalStorageKey);
  }
}

interface SignInResponse {
  token: string;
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

export interface RecordResponseItem {
  id: number;
  category: string;
  amount: number;
  description: string;
  transaction: string;
  createdAt: string;
}

export interface UpdateUser {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
}
