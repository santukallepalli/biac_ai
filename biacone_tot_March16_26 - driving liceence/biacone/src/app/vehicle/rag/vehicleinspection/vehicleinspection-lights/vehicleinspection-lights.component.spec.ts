import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleinspectionLightsComponent } from './vehicleinspection-lights.component';

describe('VehicleinspectionLightsComponent', () => {
  let component: VehicleinspectionLightsComponent;
  let fixture: ComponentFixture<VehicleinspectionLightsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleinspectionLightsComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleinspectionLightsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
