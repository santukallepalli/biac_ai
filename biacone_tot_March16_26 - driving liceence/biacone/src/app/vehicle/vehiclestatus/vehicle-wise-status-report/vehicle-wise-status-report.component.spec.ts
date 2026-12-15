import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleWiseStatusReportComponent } from './vehicle-wise-status-report.component';

describe('VehicleWiseStatusReportComponent', () => {
  let component: VehicleWiseStatusReportComponent;
  let fixture: ComponentFixture<VehicleWiseStatusReportComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleWiseStatusReportComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleWiseStatusReportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
