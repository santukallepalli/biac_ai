import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleinspectionSparesComponent } from './vehicleinspection-spares.component';

describe('VehicleinspectionSparesComponent', () => {
  let component: VehicleinspectionSparesComponent;
  let fixture: ComponentFixture<VehicleinspectionSparesComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleinspectionSparesComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleinspectionSparesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
