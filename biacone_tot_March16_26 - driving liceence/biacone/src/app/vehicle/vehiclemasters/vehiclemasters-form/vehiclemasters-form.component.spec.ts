import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclemastersFormComponent } from './vehiclemasters-form.component';

describe('VehiclemastersFormComponent', () => {
  let component: VehiclemastersFormComponent;
  let fixture: ComponentFixture<VehiclemastersFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclemastersFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclemastersFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
