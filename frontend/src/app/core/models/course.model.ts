export interface Course {
  id: number;
  title: string;
  description: string;
  category: string;
  durationMinutes: number;
  active: boolean;
}

export interface CourseRequest {
  title: string;
  description: string;
  category: string;
  durationMinutes: number;
}
