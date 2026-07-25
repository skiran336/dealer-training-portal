import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Certification } from '../models/certification.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class CertificationService {
  constructor(private http: HttpClient) {}

  myCertifications(): Observable<Certification[]> {
    return this.http.get<Certification[]>(`${environment.apiBaseUrl}/api/certifications/me`);
  }
}
