import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleentryexiststatusComponent } from './vehicleentryexiststatus.component';

describe('VehicleentryexiststatusComponent', () => {
  let component: VehicleentryexiststatusComponent;
  let fixture: ComponentFixture<VehicleentryexiststatusComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleentryexiststatusComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleentryexiststatusComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
