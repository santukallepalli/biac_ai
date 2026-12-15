import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehicleothersListComponent } from './vehicleothers-list.component';

describe('VehicleothersListComponent', () => {
  let component: VehicleothersListComponent;
  let fixture: ComponentFixture<VehicleothersListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehicleothersListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehicleothersListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
