import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclestatusreportComponent } from './vehiclestatusreport.component';

describe('VehiclestatusreportComponent', () => {
  let component: VehiclestatusreportComponent;
  let fixture: ComponentFixture<VehiclestatusreportComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclestatusreportComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclestatusreportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
