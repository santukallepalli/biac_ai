import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PollutioncertificateListComponent } from './pollutioncertificate-list.component';

describe('PollutioncertificateListComponent', () => {
  let component: PollutioncertificateListComponent;
  let fixture: ComponentFixture<PollutioncertificateListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PollutioncertificateListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PollutioncertificateListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
