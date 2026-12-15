import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleinsuranceFormComponent } from './vehicleinsurance-form.component';

describe('VehicleinsuranceFormComponent', () => {
  let component: VehicleinsuranceFormComponent;
  let fixture: ComponentFixture<VehicleinsuranceFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleinsuranceFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleinsuranceFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
