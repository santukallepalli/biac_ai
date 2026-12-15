import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclemastersListComponent } from './vehiclemasters-list.component';

describe('VehiclemastersListComponent', () => {
  let component: VehiclemastersListComponent;
  let fixture: ComponentFixture<VehiclemastersListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclemastersListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclemastersListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
