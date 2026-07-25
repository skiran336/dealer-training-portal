import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CourseService } from '../../core/services/course.service';
import { EnrollmentService } from '../../core/services/enrollment.service';
import { Course } from '../../core/models/course.model';

@Component({
  selector: 'app-course-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './course-list.component.html',
  styleUrl: './course-list.component.css'
})
export class CourseListComponent implements OnInit {
  courses = signal<Course[]>([]);
  enrolledIds = signal<Set<number>>(new Set());
  loading = signal(true);

  constructor(private courseService: CourseService, private enrollmentService: EnrollmentService) {}

  ngOnInit(): void {
    this.courseService.listCourses().subscribe((data) => {
      this.courses.set(data);
      this.loading.set(false);
    });
    this.enrollmentService.myEnrollments().subscribe((data) => {
      this.enrolledIds.set(new Set(data.map((e) => e.course.id)));
    });
  }

  enroll(courseId: number): void {
    this.enrollmentService.enroll(courseId).subscribe(() => {
      this.enrolledIds.update((set) => new Set(set).add(courseId));
    });
  }

  isEnrolled(courseId: number): boolean {
    return this.enrolledIds().has(courseId);
  }
}
