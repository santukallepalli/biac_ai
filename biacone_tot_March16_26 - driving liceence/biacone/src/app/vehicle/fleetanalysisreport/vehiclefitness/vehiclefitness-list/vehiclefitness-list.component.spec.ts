import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclefitnessListComponent } from './vehiclefitness-list.component';

describe('VehiclefitnessListComponent', () => {
  let component: VehiclefitnessListComponent;
  let fixture: ComponentFixture<VehiclefitnessListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclefitnessListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclefitnessListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
