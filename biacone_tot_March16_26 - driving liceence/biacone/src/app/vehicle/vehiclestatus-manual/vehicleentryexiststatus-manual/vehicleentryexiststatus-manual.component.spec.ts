import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleentryexiststatusManualComponent } from './vehicleentryexiststatus-manual.component';

describe('VehicleentryexiststatusManualComponent', () => {
  let component: VehicleentryexiststatusManualComponent;
  let fixture: ComponentFixture<VehicleentryexiststatusManualComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleentryexiststatusManualComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleentryexiststatusManualComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
