import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleinspectionExteriorComponent } from './vehicleinspection-exterior.component';

describe('VehicleinspectionExteriorComponent', () => {
  let component: VehicleinspectionExteriorComponent;
  let fixture: ComponentFixture<VehicleinspectionExteriorComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleinspectionExteriorComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleinspectionExteriorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
