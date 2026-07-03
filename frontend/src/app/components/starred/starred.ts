import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MessageService } from '../../services/message';
import { GroupService } from '../../services/group';
import { Message } from '../../models/message.model';
import { GroupMessage } from '../../models/group.model';

@Component({
  selector: 'app-starred',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './starred.html',
  styleUrl: './starred.scss'
})
export class Starred implements OnInit {
  messages: Message[] = [];
  groupMessages: GroupMessage[] = [];

  constructor(
    private messageService: MessageService,
    private groupService: GroupService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.messageService.getStarredMessages().subscribe({
      next: (data) => {
        this.messages = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });

    this.groupService.getStarredMessages().subscribe({
      next: (data) => {
        this.groupMessages = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }
}
