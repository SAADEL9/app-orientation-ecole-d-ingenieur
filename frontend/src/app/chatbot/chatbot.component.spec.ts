import { TestBed } from '@angular/core/testing';
import { ChatbotComponent } from './chatbot.component';

describe('ChatbotComponent', () => {
  function creer() {
    const fixture = TestBed.createComponent(ChatbotComponent);
    fixture.detectChanges();
    return fixture;
  }

  it('ouvre et ferme le panneau du coach', () => {
    const fixture = creer();
    const el: HTMLElement = fixture.nativeElement;
    expect(el.querySelector('.panel')).toBeNull();

    (el.querySelector('.fab') as HTMLButtonElement).click();
    fixture.detectChanges();
    expect(el.querySelector('.panel')).not.toBeNull();

    (el.querySelector('.panel .close') as HTMLButtonElement).click();
    fixture.detectChanges();
    expect(el.querySelector('.panel')).toBeNull();
  });
});
