import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclefitnessFormComponent } from './vehiclefitness-form.component';

describe('VehiclefitnessFormComponent', () => {
  let component: VehiclefitnessFormComponent;
  let fixture: ComponentFixture<VehiclefitnessFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclefitnessFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclefitnessFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
