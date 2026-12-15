import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleothersFormComponent } from './vehicleothers-form.component';

describe('VehicleothersFormComponent', () => {
  let component: VehicleothersFormComponent;
  let fixture: ComponentFixture<VehicleothersFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleothersFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleothersFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
