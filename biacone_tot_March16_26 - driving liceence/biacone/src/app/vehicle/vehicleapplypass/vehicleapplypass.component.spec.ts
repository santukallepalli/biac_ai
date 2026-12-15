import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleapplypassComponent } from './vehicleapplypass.component';

describe('VehicleapplypassComponent', () => {
  let component: VehicleapplypassComponent;
  let fixture: ComponentFixture<VehicleapplypassComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleapplypassComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleapplypassComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
