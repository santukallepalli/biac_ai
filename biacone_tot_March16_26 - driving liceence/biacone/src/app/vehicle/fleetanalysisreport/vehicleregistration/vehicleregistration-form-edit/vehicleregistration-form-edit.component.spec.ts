import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleregistrationFormEditComponent } from './vehicleregistration-form-edit.component';

describe('VehicleregistrationFormEditComponent', () => {
  let component: VehicleregistrationFormEditComponent;
  let fixture: ComponentFixture<VehicleregistrationFormEditComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleregistrationFormEditComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleregistrationFormEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
