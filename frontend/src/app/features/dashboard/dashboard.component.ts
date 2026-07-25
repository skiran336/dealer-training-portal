import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { EnrollmentService } from '../../core/services/enrollment.service';
import { CertificationService } from '../../core/services/certification.service';
import { Enrollment } from '../../core/models/enrollment.model';
import { Certification } from '../../core/models/certification.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  enrollments = signal<Enrollment[]>([]);
  certifications = signal<Certification[]>([]);
  loading = signal(true);

  constructor(
    public auth: AuthService,
    private enrollmentService: EnrollmentService,
    private certificationService: CertificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.enrollmentService.myEnrollments().subscribe((data) => this.enrollments.set(data));
    this.certificationService.myCertifications().subscribe((data) => {
      this.certifications.set(data);
      this.loading.set(false);
    });
  }

  markProgress(courseId: number, percent: number): void {
    this.enrollmentService.updateProgress(courseId, percent).subscribe((updated) => {
      this.enrollments.update((list) =>
        list.map((e) => (e.course.id === courseId ? updated : e))
      );
      // Refresh certifications in case this completion just issued a new one.
      this.certificationService.myCertifications().subscribe((data) => this.certifications.set(data));
    });
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
