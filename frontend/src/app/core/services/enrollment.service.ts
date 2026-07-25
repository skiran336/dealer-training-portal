import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Enrollment } from '../models/enrollment.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class EnrollmentService {
  constructor(private http: HttpClient) {}

  myEnrollments(): Observable<Enrollment[]> {
    return this.http.get<Enrollment[]>(`${environment.apiBaseUrl}/api/enrollments/me`);
  }

  enroll(courseId: number): Observable<Enrollment> {
    return this.http.post<Enrollment>(`${environment.apiBaseUrl}/api/enrollments/${courseId}`, {});
  }

  updateProgress(courseId: number, progressPercent: number): Observable<Enrollment> {
    return this.http.put<Enrollment>(`${environment.apiBaseUrl}/api/enrollments/${courseId}/progress`, {
      progressPercent
    });
  }
}
