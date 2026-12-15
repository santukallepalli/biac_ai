import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { FirmregistrationComponent } from './firmregistration.component';

describe('FirmregistrationComponent', () => {
  let component: FirmregistrationComponent;
  let fixture: ComponentFixture<FirmregistrationComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ FirmregistrationComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FirmregistrationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
