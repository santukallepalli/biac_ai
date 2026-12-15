import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PollutioncertificateComponent } from './pollutioncertificate.component';

describe('PollutioncertificateComponent', () => {
  let component: PollutioncertificateComponent;
  let fixture: ComponentFixture<PollutioncertificateComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PollutioncertificateComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PollutioncertificateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
