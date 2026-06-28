import { Component, OnInit } from '@angular/core';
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

  constructor(private messageService: MessageService) {}

  ngOnInit(): void {
    this.messageService.getStarredMessages().subscribe({
      next: (data) => this.messages = data,
      error: (err) => console.error(err)
    });
  }
}
