import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclestatusnotavailableComponent } from './vehiclestatusnotavailable.component';

describe('VehiclestatusnotavailableComponent', () => {
  let component: VehiclestatusnotavailableComponent;
  let fixture: ComponentFixture<VehiclestatusnotavailableComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclestatusnotavailableComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclestatusnotavailableComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
