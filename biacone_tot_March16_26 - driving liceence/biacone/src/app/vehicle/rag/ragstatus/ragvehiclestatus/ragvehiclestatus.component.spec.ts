import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { RagvehiclestatusComponent } from './ragvehiclestatus.component';

describe('RagvehiclestatusComponent', () => {
  let component: RagvehiclestatusComponent;
  let fixture: ComponentFixture<RagvehiclestatusComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ RagvehiclestatusComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RagvehiclestatusComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
