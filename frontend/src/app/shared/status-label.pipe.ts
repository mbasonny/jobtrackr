import { Pipe, PipeTransform } from '@angular/core';
import { ApplicationStatus, STATUS_LABELS } from '../core/model';

@Pipe({ name: 'statusLabel', standalone: true })
export class StatusLabelPipe implements PipeTransform {
  transform(status: ApplicationStatus | null | undefined): string {
    return status ? STATUS_LABELS[status] : '';
  }
}
