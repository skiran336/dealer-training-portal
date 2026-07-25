import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CourseService } from '../../core/services/course.service';
import { Course } from '../../core/models/course.model';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.css'
})
export class AdminComponent implements OnInit {
  courses = signal<Course[]>([]);
  editingId = signal<number | null>(null);
  successMessage = signal<string | null>(null);
  form: ReturnType<FormBuilder['group']>;

  constructor(private fb: FormBuilder, private courseService: CourseService) {
    this.form = this.fb.group({
      title: ['', Validators.required],
      description: [''],
      category: [''],
      durationMinutes: [30, [Validators.required, Validators.min(1)]]
    });
  }

  ngOnInit(): void {
    this.loadCourses();
  }

  loadCourses(): void {
    this.courseService.listCourses().subscribe((data) => this.courses.set(data));
  }

  edit(course: Course): void {
    this.editingId.set(course.id);
    this.form.patchValue(course);
  }

  cancelEdit(): void {
    this.editingId.set(null);
    this.form.reset({ durationMinutes: 30 });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload = {
      title: this.form.value.title ?? '',
      description: this.form.value.description ?? '',
      category: this.form.value.category ?? '',
      durationMinutes: this.form.value.durationMinutes ?? 30
    };

    const editingId = this.editingId();
    const request$ = editingId
      ? this.courseService.updateCourse(editingId, payload)
      : this.courseService.createCourse(payload);

    request$.subscribe(() => {
      this.successMessage.set(editingId ? 'Course updated.' : 'Course created.');
      this.cancelEdit();
      this.loadCourses();
      setTimeout(() => this.successMessage.set(null), 2500);
    });
  }

  remove(id: number): void {
    if (!confirm('Deactivate this course?')) return;
    this.courseService.deleteCourse(id).subscribe(() => this.loadCourses());
  }
}
