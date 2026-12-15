import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclefitnessFormEditComponent } from './vehiclefitness-form-edit.component';

describe('VehiclefitnessFormEditComponent', () => {
  let component: VehiclefitnessFormEditComponent;
  let fixture: ComponentFixture<VehiclefitnessFormEditComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclefitnessFormEditComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclefitnessFormEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
