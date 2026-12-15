import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleregistrationListComponent } from './vehicleregistration-list.component';

describe('VehicleregistrationListComponent', () => {
  let component: VehicleregistrationListComponent;
  let fixture: ComponentFixture<VehicleregistrationListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleregistrationListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleregistrationListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
