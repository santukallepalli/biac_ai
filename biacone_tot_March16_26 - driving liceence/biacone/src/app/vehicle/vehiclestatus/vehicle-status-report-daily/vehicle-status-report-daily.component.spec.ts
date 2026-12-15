import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleStatusReportDailyComponent } from './vehicle-status-report-daily.component';

describe('VehicleStatusReportDailyComponent', () => {
  let component: VehicleStatusReportDailyComponent;
  let fixture: ComponentFixture<VehicleStatusReportDailyComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleStatusReportDailyComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleStatusReportDailyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
