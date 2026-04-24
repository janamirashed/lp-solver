import { Component, OnInit } from '@angular/core';
import { RouterOutlet, RouterLink, Router, NavigationEnd } from '@angular/router';
import { CommonModule } from '@angular/common';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent implements OnInit {
  activeTabIndex = 0;

  constructor(private router: Router) {}

  ngOnInit() {
    // Set initial tab on load
    this.updateTab(this.router.url);

    this.router.events
      .pipe(filter(e => e instanceof NavigationEnd))
      .subscribe((e: any) => this.updateTab(e.urlAfterRedirects));
  }

  private updateTab(url: string) {
    this.activeTabIndex = url.startsWith('/results') ? 1 : 0;
  }

  goTo(index: number, path: string) {
    this.activeTabIndex = index;
    this.router.navigate([path]);
  }
}
