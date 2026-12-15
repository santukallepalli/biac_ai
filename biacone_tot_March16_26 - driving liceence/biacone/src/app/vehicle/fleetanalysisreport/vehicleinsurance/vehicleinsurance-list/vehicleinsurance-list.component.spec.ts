import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleinsuranceListComponent } from './vehicleinsurance-list.component';

describe('VehicleinsuranceListComponent', () => {
  let component: VehicleinsuranceListComponent;
  let fixture: ComponentFixture<VehicleinsuranceListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleinsuranceListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleinsuranceListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
