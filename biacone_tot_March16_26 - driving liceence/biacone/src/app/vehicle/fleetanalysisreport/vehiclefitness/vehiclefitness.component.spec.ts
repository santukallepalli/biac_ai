import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclefitnessComponent } from './vehiclefitness.component';

describe('VehiclefitnessComponent', () => {
  let component: VehiclefitnessComponent;
  let fixture: ComponentFixture<VehiclefitnessComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclefitnessComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclefitnessComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
