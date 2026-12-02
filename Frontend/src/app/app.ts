import { Component, signal } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { API_CONFIG } from './core/config/api.config';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly title = signal('EduQuiz');
  protected readonly usingMockBackend = API_CONFIG.useMockBackend;
}
