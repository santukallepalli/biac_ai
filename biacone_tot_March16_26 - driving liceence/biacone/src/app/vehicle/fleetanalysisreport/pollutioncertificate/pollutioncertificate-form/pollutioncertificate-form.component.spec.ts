import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PollutioncertificateFormComponent } from './pollutioncertificate-form.component';

describe('PollutioncertificateFormComponent', () => {
  let component: PollutioncertificateFormComponent;
  let fixture: ComponentFixture<PollutioncertificateFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PollutioncertificateFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PollutioncertificateFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
