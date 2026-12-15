import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclesdetailsComponent } from './vehiclesdetails.component';

describe('VehiclesdetailsComponent', () => {
  let component: VehiclesdetailsComponent;
  let fixture: ComponentFixture<VehiclesdetailsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclesdetailsComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclesdetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
