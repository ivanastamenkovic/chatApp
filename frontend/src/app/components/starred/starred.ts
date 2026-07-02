import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MessageService } from '../../services/message';
import { Message } from '../../models/message.model';

@Component({
  selector: 'app-starred',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './starred.html',
  styleUrl: './starred.scss'
})
export class Starred implements OnInit {
  messages: Message[] = [];

  constructor(
    private messageService: MessageService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.messageService.getStarredMessages().subscribe({
      next: (data) => {
        console.log('Starred messages:', data);
        this.messages = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }
}
