import { Course } from './course.model';

export interface Enrollment {
  id: number;
  course: Course;
  progressPercent: number;
  status: 'IN_PROGRESS' | 'COMPLETED';
  enrolledAt: string;
  completedAt: string | null;
}
