import { Course } from './course.model';

export interface Certification {
  id: number;
  course: Course;
  certificateCode: string;
  issuedAt: string;
}
