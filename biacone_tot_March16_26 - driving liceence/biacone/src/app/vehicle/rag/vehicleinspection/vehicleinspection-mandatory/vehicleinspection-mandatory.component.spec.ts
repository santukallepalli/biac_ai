import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleinspectionMandatoryComponent } from './vehicleinspection-mandatory.component';

describe('VehicleinspectionMandatoryComponent', () => {
  let component: VehicleinspectionMandatoryComponent;
  let fixture: ComponentFixture<VehicleinspectionMandatoryComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleinspectionMandatoryComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleinspectionMandatoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
