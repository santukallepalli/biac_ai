import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclepassprintComponent } from './vehiclepassprint.component';

describe('VehiclepassprintComponent', () => {
  let component: VehiclepassprintComponent;
  let fixture: ComponentFixture<VehiclepassprintComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclepassprintComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclepassprintComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
