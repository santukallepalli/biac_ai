import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleinspectionMechanicalComponent } from './vehicleinspection-mechanical.component';

describe('VehicleinspectionMechanicalComponent', () => {
  let component: VehicleinspectionMechanicalComponent;
  let fixture: ComponentFixture<VehicleinspectionMechanicalComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleinspectionMechanicalComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleinspectionMechanicalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
