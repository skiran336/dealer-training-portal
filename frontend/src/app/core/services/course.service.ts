import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Course, CourseRequest } from '../models/course.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class CourseService {
  constructor(private http: HttpClient) {}

  listCourses(): Observable<Course[]> {
    return this.http.get<Course[]>(`${environment.apiBaseUrl}/api/courses`);
  }

  getCourse(id: number): Observable<Course> {
    return this.http.get<Course>(`${environment.apiBaseUrl}/api/courses/${id}`);
  }

  createCourse(request: CourseRequest): Observable<Course> {
    return this.http.post<Course>(`${environment.apiBaseUrl}/api/admin/courses`, request);
  }

  updateCourse(id: number, request: CourseRequest): Observable<Course> {
    return this.http.put<Course>(`${environment.apiBaseUrl}/api/admin/courses/${id}`, request);
  }

  deleteCourse(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiBaseUrl}/api/admin/courses/${id}`);
  }
}
