import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleinsuranceFormEditComponent } from './vehicleinsurance-form-edit.component';

describe('VehicleinsuranceFormEditComponent', () => {
  let component: VehicleinsuranceFormEditComponent;
  let fixture: ComponentFixture<VehicleinsuranceFormEditComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleinsuranceFormEditComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleinsuranceFormEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
