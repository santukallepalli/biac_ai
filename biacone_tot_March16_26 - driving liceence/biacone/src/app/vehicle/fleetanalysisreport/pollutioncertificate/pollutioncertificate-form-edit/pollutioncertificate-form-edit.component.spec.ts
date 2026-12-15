import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PollutioncertificateFormEditComponent } from './pollutioncertificate-form-edit.component';

describe('PollutioncertificateFormEditComponent', () => {
  let component: PollutioncertificateFormEditComponent;
  let fixture: ComponentFixture<PollutioncertificateFormEditComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PollutioncertificateFormEditComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PollutioncertificateFormEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
