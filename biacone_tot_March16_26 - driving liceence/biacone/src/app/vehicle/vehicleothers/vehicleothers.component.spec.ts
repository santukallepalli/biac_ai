import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleothersComponent } from './vehicleothers.component';

describe('VehicleothersComponent', () => {
  let component: VehicleothersComponent;
  let fixture: ComponentFixture<VehicleothersComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleothersComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleothersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
