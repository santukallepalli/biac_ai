import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclemastersComponent } from './vehiclemasters.component';

describe('VehiclemastersComponent', () => {
  let component: VehiclemastersComponent;
  let fixture: ComponentFixture<VehiclemastersComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclemastersComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclemastersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
