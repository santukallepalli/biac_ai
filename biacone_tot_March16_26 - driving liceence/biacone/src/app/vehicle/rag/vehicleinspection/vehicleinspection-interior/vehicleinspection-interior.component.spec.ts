import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleinspectionInteriorComponent } from './vehicleinspection-interior.component';

describe('VehicleinspectionInteriorComponent', () => {
  let component: VehicleinspectionInteriorComponent;
  let fixture: ComponentFixture<VehicleinspectionInteriorComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleinspectionInteriorComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleinspectionInteriorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
