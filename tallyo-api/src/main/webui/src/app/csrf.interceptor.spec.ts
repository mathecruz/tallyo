import { TestBed } from '@angular/core/testing';
import {
  HttpClient,
  provideHttpClient,
  withInterceptors,
} from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';

import { csrfInterceptor } from './csrf.interceptor';

describe('csrfInterceptor', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([csrfInterceptor])),
        provideHttpClientTesting(),
      ],
    });
  });

  it('should send the header that the API requires', () => {
    TestBed.inject(HttpClient).post('/api/records', {}).subscribe();

    const { request } = TestBed.inject(HttpTestingController).expectOne(
      '/api/records',
    );
    expect(request.headers.get('X-Requested-With')).toBe('tallyo');
  });
});
