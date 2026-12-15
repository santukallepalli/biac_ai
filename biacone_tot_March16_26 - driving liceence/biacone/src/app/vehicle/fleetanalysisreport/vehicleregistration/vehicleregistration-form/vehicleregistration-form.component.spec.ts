import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleregistrationFormComponent } from './vehicleregistration-form.component';

describe('VehicleregistrationFormComponent', () => {
  let component: VehicleregistrationFormComponent;
  let fixture: ComponentFixture<VehicleregistrationFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleregistrationFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleregistrationFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
